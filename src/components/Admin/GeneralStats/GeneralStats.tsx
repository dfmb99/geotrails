import React, {CSSProperties, FC, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {dispatchToProps, idiomToProps, StoreProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {stats} from "../../../http/http";
import './GeneralStats.css'
import {GoDatabase, IoMdPower, MdStorage} from "react-icons/all";
import {Avatar, Paper, Table, TableBody, TableCell, TableHead, TableRow} from "@material-ui/core";
import {Datastore} from "../../../http/httpTypes";

interface IProps extends RouteComponentProps<any>, StoreProps {

}

const icon: CSSProperties = {
    backgroundColor: 'white',
    color: '#3e8e41',
    height: '80%',
    width: '80%'
}

const GeneralStats: FC<IProps> = (props: IProps) => {

    const [set, setSet] = useState<number>(-1)
    const [datastore, setDatastore] = useState<Datastore[]>([])

    useEffect(() => {
        if (props.token !== '')
            stats(props.token, "datastore", 'pt').then(
                res => {
                    let array : Datastore[] = []
                    array.push({key: "global", details: res.data.global})
                    setDatastore(array)
                }
            )
    }, [props.token])

    return (
        <div className='gen-stats-wrapper'>
            <div className='panel-wrapper'>
                <div className='panel-type-wrapper'>
                    <Avatar className='panel-avatar-wrapper'><GoDatabase style={icon}/></Avatar>
                    <p>Google Cloud Datastore</p>
                </div>
                <div className='panel-type-wrapper'>
                    <Avatar className='panel-avatar-wrapper'><IoMdPower style={icon}/></Avatar>
                    <p>Google Cloud App Engine</p>
                </div>
                <div className='panel-type-wrapper'>
                    <Avatar className='panel-avatar-wrapper'><MdStorage style={icon}/></Avatar>
                    <p>Google Cloud Storage</p>
                </div>
            </div>
            <div className='display-wrapper'>
                {set === -1 ?
                    <Paper className='stats-content-wrapper'>
                        <Table>
                            <TableHead>
                                <TableRow className='stats-firstRow-wrapper'>
                                    <TableCell>{props.idiom.genStats.entity}</TableCell>
                                    <TableCell>{props.idiom.genStats.count}</TableCell>
                                    <TableCell>{props.idiom.genStats.bytes}</TableCell>
                                    <TableCell>{props.idiom.genStats.indexes}</TableCell>
                                    <TableCell>{props.idiom.genStats.indexBytes}</TableCell>
                                    <TableCell>{props.idiom.genStats.compIndexes}</TableCell>
                                    <TableCell>{props.idiom.genStats.compBytes}</TableCell>
                                </TableRow>
                            </TableHead>
                            <TableBody>
                                {datastore.map((value) => (
                                    <TableRow>
                                        <TableCell>{value.key}</TableCell>
                                        <TableCell>{value.details.count}</TableCell>
                                        <TableCell>{value.details.bytes}</TableCell>
                                        <TableCell>{value.details.indexes}</TableCell>
                                        <TableCell>{value.details.indexBytes}</TableCell>
                                        <TableCell>{value.details.compositeIndexes}</TableCell>
                                        <TableCell>{value.details.compositeBytes}</TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </Paper>
                    : null
                }
            </div>
        </div>
    )
}

export default connect(idiomToProps, dispatchToProps)(GeneralStats);
  