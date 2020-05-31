import React, {FC, useEffect, useState} from 'react';
import {Paper, Table, TableBody, TableCell, TableHead, TableRow} from "@material-ui/core";
import {StateProps, stateToProps} from "../../../../store/appStore";
import {connect} from "react-redux";
import {DatastoreDetails} from "../../../../http/httpTypes";
import './Datastore.css'
import {stats} from "../../../../http/http";

interface IProps extends StateProps {
    selected: boolean
}

const Datastore: FC<IProps> = (props) => {

    const [datastore, setDatastore] = useState<DatastoreDetails[]>([])

    useEffect(() => {
        if (props.token !== '' && props.selected && datastore.length === 0)
            stats(props.token, "datastore", 'pt').then(
                res => {
                    setDatastore(res.data)
                }
            )
    }, [props.token, props.selected])

    const unit = (val: number) => {
        if (val > 1000)
            return (val / 1000) + " Kb"
        if (val > 1000000)
            return (val / 1000000) + " Mb"
        if (val > 1000000000)
            return (val / 1000000000) + " Gb"
        return val + " bytes"
    }

    return (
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
                    {datastore.map((value, index) => (
                        <TableRow className={index === datastore.length - 1 ? 'stats-firstRow-wrapper' : ''}>
                            <TableCell>{value.kind}</TableCell>
                            <TableCell>{value.count}</TableCell>
                            <TableCell>{unit(value.bytes)}</TableCell>
                            <TableCell>{value.indexes}</TableCell>
                            <TableCell>{unit(value.indexBytes)}</TableCell>
                            <TableCell>{value.compositeIndexes}</TableCell>
                            <TableCell>{unit(value.compositeBytes)}</TableCell>
                        </TableRow>
                    ))}
                </TableBody>
            </Table>
        </Paper>
    );
}

export default connect(stateToProps)(Datastore);
  